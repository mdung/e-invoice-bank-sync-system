import { useQuery } from '@tanstack/react-query'
import { Paper, Typography, Box } from '@mui/material'
import { api } from '../../api/axios'

export default function Reports() {
  const { data: dashboard } = useQuery({
    queryKey: ['dashboard'],
    queryFn: async () => {
      const response = await api.get('/reports/dashboard')
      return response.data.data
    },
  })

  const { data: overdue = [] } = useQuery({
    queryKey: ['overdue'],
    queryFn: async () => {
      const response = await api.get('/reports/overdue')
      return response.data.data
    },
  })

  return (
    <div>
      <Typography variant="h4" gutterBottom>
        Reports
      </Typography>
      <Box display="grid" gridTemplateColumns="repeat(2, 1fr)" gap={2} sx={{ mt: 2 }}>
        <Paper sx={{ p: 3 }}>
          <Typography variant="h6" gutterBottom>Dashboard Statistics</Typography>
          <Typography>Total Invoices This Month: {dashboard?.totalInvoicesThisMonth || 0}</Typography>
          <Typography>Unpaid Invoices: {dashboard?.unpaidInvoices || 0}</Typography>
          <Typography>Total Amount: ${dashboard?.totalAmountThisMonth || 0}</Typography>
          <Typography>Reconciliation Rate: {dashboard?.reconciliationRate || 0}%</Typography>
        </Paper>
        <Paper sx={{ p: 3 }}>
          <Typography variant="h6" gutterBottom>Overdue Invoices</Typography>
          <Typography>Count: {overdue.length}</Typography>
        </Paper>
      </Box>
    </div>
  )
}

